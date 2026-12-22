# otel-profiling-java-image

Container image of the [Pyroscope extension](https://github.com/grafana/otel-profiling-java) for the OpenTelemetry Java
agent, for `linux/amd64` and `linux/arm64`.

Grafana publishes the extension as a jar. The OpenTelemetry Operator loads Java agent extensions from an image, so this
repository puts the jar in one. With it, you can:

- Profile the CPU, allocations, and locks of a JVM without changing the application image.
- Jump from a trace span to its profile in Grafana.
- Profile pods that run in a user namespace (`hostUsers: false`), because the profiler runs inside the JVM.

## Usage

```
ghcr.io/evil8io/images/pyroscope-otel-javaagent-extension:<version>
```

Add the image to the `Instrumentation` in the namespace of your workload:

```yaml
apiVersion: opentelemetry.io/v1alpha1
kind: Instrumentation
metadata:
  name: java
spec:
  java:
    extensions:
      - image: ghcr.io/evil8io/images/pyroscope-otel-javaagent-extension:v2.2.0
        dir: /extensions
    env:
      - name: PYROSCOPE_SERVER_ADDRESS
        value: http://pyroscope.example.svc:4040
      - name: PYROSCOPE_PROFILER_ALLOC
        value: 512k
      - name: PYROSCOPE_PROFILER_LOCK
        value: 10ms
```

Only CPU profiling is on by default. The last two variables turn on allocation and lock profiling.

Then annotate the pod template of your workload and give its profiles a name:

```yaml
template:
  metadata:
    annotations:
      instrumentation.opentelemetry.io/inject-java: "true"
  spec:
    containers:
      - name: shop
        env:
          - name: PYROSCOPE_APPLICATION_NAME
            value: shop
```

Without `PYROSCOPE_APPLICATION_NAME`, the profiles get a random name that changes with each restart.

The profiler needs a writable `/tmp`. With `readOnlyRootFilesystem: true`, mount an `emptyDir` there. Otherwise the whole
Java agent fails to start, and you lose the traces too.

See the Grafana docs for the
[profiler settings](https://grafana.com/docs/pyroscope/latest/configure-client/language-sdks/java/) and the
[span settings](https://grafana.com/docs/pyroscope/latest/configure-client/trace-span-profiles/java-span-profiles/).

### From a span to its profile

- Send the traces to Tempo and set up
  [Trace to profiles](https://grafana.com/docs/grafana/latest/datasources/tempo/configure-tempo-data-source/configure-trace-to-profiles/)
  in Grafana.
- Set `PYROSCOPE_APPLICATION_NAME` to the `service.name` of the spans.
- Add the other tags of that setup to the profiles with `PYROSCOPE_LABELS`, for example `service_namespace=shop`.

By default, only the first span in each service has a profile.

## Versions

The image tag is the release tag of the extension. A tag is rebuilt when the base image is updated, so pin the digest if
you need an immutable image.

Each build is tested with a recent release of the OpenTelemetry Java agent: a JVM loads both jars and has to push a
profile. See [`test/compose.yaml`](test/compose.yaml) for the exact version.

## License

[Apache License 2.0](LICENSE). The image also contains third-party software under other licenses, including BusyBox under
the GPL.

This repository is not affiliated with, or endorsed by, Grafana Labs or the OpenTelemetry project.
