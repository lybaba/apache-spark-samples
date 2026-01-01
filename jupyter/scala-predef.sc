cat > /opt/almond/scala-predef.sc <<'SCALA'
import org.apache.spark.sql.SparkSession

lazy val spark: SparkSession =
  SparkSession.builder()
    .appName(\"scala-notebook\")
    .master(sys.env.getOrElse(\"SPARK_MASTER\", \"spark://spark-master:7077\"))
    .getOrCreate()

println(\"[predef] Spark ready: \" + spark.version)
SCALA