FROM apache/spark:4.1.0-scala2.13-java21-python3-r-ubuntu

USER root

# Ensure pip exists + install JupyterLab
RUN python3 -m ensurepip --upgrade || true \
 && python3 -m pip install --no-cache-dir -U pip \
 && python3 -m pip install --no-cache-dir jupyterlab ipykernel

# Create workspace dir (will be bind-mounted anyway)
RUN mkdir -p /workspace/notebooks /workspace/data /workspace/apps \
 && chmod -R 777 /workspace

EXPOSE 8888
