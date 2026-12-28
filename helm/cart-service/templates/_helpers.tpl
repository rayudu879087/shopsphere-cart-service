{{- define "app.name" -}}
{{- .Chart.Name }}
{{- end }}

{{- define "app.runtimeEnv" -}}
- name: SERVER_PORT
  value: "8003"
- name: AWS_REGION
  value: {{ .Values.awsRegion | default "us-east-1" | quote }}
- name: REDIS_ENABLED
  value: "true"
- name: REDIS_TLS
  value: "true"
- name: REDIS_HOST
  valueFrom:
    secretKeyRef:
      name: cart-redis
      key: host
- name: REDIS_PORT
  valueFrom:
    secretKeyRef:
      name: cart-redis
      key: port
- name: REDIS_USERNAME
  valueFrom:
    secretKeyRef:
      name: cart-redis
      key: username
- name: REDIS_REPLICATION_GROUP_ID
  valueFrom:
    secretKeyRef:
      name: cart-redis
      key: replication_group_id

- name: OTEL_SERVICE_NAME
  value: {{ .Chart.Name | quote }}
- name: OTEL_EXPORTER_OTLP_ENDPOINT
  value: http://adot-collector.kube-system.svc.cluster.local:4318
- name: OTEL_EXPORTER_OTLP_PROTOCOL
  value: http/protobuf
- name: OTEL_TRACES_EXPORTER
  value: otlp
- name: OTEL_METRICS_EXPORTER
  value: none
- name: OTEL_LOGS_EXPORTER
  value: none
- name: OTEL_PROPAGATORS
  value: tracecontext,baggage

{{- end }}
