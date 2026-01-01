FROM apache/spark:4.1.0-scala2.13-java21-python3-r-ubuntu

USER root

# ---------- Python + Jupyter ----------
RUN python3 -m ensurepip --upgrade || true \
 && python3 -m pip install --no-cache-dir -U pip \
 && python3 -m pip install --no-cache-dir jupyterlab ipykernel

# Make PySpark importable for any process (docker exec, notebooks, etc.)
ENV SPARK_HOME=/opt/spark
ENV PYTHONPATH=/opt/spark/python:/opt/spark/python/lib

# ---------- Tools ----------
RUN apt-get update && apt-get install -y --no-install-recommends \
      curl ca-certificates gzip \
 && rm -rf /var/lib/apt/lists/*

# ---------- Coursier (cs) ----------
RUN curl -fL https://github.com/coursier/coursier/releases/latest/download/cs-x86_64-pc-linux.gz \
  | gunzip -c > /usr/local/bin/cs \
 && chmod +x /usr/local/bin/cs

# IMPORTANT: use repo.maven.apache.org (often works when repo1.maven.org is blocked)
ENV COURSIER_REPOSITORIES="central|https://repo.maven.apache.org/maven2"

# ---------- Scala 2.13 Almond kernel (installed at build time) ----------
# Spark 4.1 image uses Scala 2.13 => install a Scala 2.13 Almond kernel
RUN cs launch --fork almond --scala 2.13.17 -- \
      --install --global --id scala213 --display-name "Scala 2.13 (Almond)" --extra-repository repository.apache.org

# ---------- Predef: load Spark jars from /opt/spark/jars (offline) ----------
RUN mkdir -p /opt/almond
RUN cat > /opt/almond/scala-predef.sc <<'SCALA'
import org.apache.spark.sql.SparkSession
lazy val spark: SparkSession =
  SparkSession.builder()
    .appName("scala-notebook")
    .master(sys.env.getOrElse("SPARK_MASTER", "spark://spark-master:7077"))
    .getOrCreate()

println("[predef] Spark ready: " + spark.version)
SCALA

# Patch the scala213 kernel to always run the predef at startup
RUN python3 - <<'PY'
import json, pathlib
k = pathlib.Path("/usr/local/share/jupyter/kernels/scala213/kernel.json")
data = json.loads(k.read_text())
argv = data["argv"]
if "--predef" not in argv:
    i = argv.index("--connection-file")
    argv[i:i] = ["--predef", "/opt/almond/scala-predef.sc"]


if '--extra-class-path' not in argv:
    i = argv.index('--connection-file')
    argv[i:i] = ['--extra-class-path', '/opt/spark/jars/*']

data["argv"] = argv
data["display_name"] = "Scala 2.13 (Almond + Spark local jars)"
k.write_text(json.dumps(data, indent=2))
print("Patched", k)
PY

# Workspace
RUN mkdir -p /workspace/notebooks /workspace/data /workspace/apps \
 && chmod -R 777 /workspace

EXPOSE 8888
