# Cloud Run Deployment

This generated service includes GitHub Actions CI/CD for Google Cloud Run.

## Generated Values

| Setting | Value |
| --- | --- |
| GCP project | `probestack-prod` |
| Region | `us-central1` |
| Service name | `demo-service-002` |
| Service account | `github-actions-forgecrux@probestack-prod.iam.gserviceaccount.com` |
| Workload identity provider | `projects/861433193200/locations/global/workloadIdentityPools/github-pool/providers/github-provider` |
| Artifact Registry host | `us-central1-docker.pkg.dev` |
| Artifact Registry repository | `probestack-prod/probestack-prod-apps` |

## Required GCP Setup

Before the workflow can deploy, confirm these resources exist:

1. A Google Cloud project with Cloud Run, Artifact Registry, IAM Credentials, and Cloud Build APIs enabled.
2. An Artifact Registry Docker repository matching the generated workflow values.
3. A deployer service account with permissions to push images and deploy Cloud Run services.
4. A Workload Identity Federation provider that trusts this GitHub repository.

## Local Docker Build

```bash
docker build -t demo-service-002:local .
docker run --rm -p 8080:8080 demo-service-002:local
```

## Manual Cloud Run Deploy

```bash
IMAGE=us-central1-docker.pkg.dev/probestack-prod/probestack-prod-apps/demo-service-002:manual

docker build -t ${IMAGE} .
docker push ${IMAGE}

gcloud run deploy demo-service-002 \
  --image=${IMAGE} \
  --platform=managed \
  --region=us-central1 \
  --allow-unauthenticated \
  --port=8080
```

## GitHub Actions

The workflow at `.github/workflows/ci-cd.yml` is a short caller of the shared
`ForgeCrux/pipeline-template/.github/workflows/cloud-run.yaml`. It runs on every push to the service's branches and deploys the
latest commit to Cloud Run: validate, build, test, package, build and push the image, deploy, and a health check. The steps live in
the shared workflow, so a fix there reaches this service without regenerating it.

It can also be started by hand (`workflow_dispatch`); the optional `flow_change_id` input is a UUID for that run.

### Secrets

The caller passes these secrets to the shared workflow, so they must be available to this repository:

| Secret | Used for |
| --- | --- |
| `GH_TOKEN` | Reading `ForgeCrux/pipeline-template` (it is private, and the repository's own token cannot read it) |
| `PROB_SERVICE_TOKEN_URL`, `PROB_SERVICE_TOKEN_CLIENT_ID`, `PROB_SERVICE_TOKEN_CLIENT_SECRET`, `PROB_SERVICE_TOKEN_TENANT_ID` | Reporting stages and logs to ForgeSphere |

The shared workflow must also be allowed for this repository: in `ForgeCrux/pipeline-template`, Settings, Actions, Access.

### Repository variables (optional)

The generated values above are written into the caller. A repository variable of the same purpose overrides them without
regenerating: `RESOURCE_ID`, `GCP_PROJECT_ID`, `CLOUD_RUN_SERVICE_NAME`, `GCP_SERVICE_ACCOUNT`,
`GCP_WORKLOAD_IDENTITY_PROVIDER`, `ARTIFACT_REGISTRY_REPOSITORY`, `ARTIFACT_REGISTRY_HOST` and `CLOUD_RUN_REGION`.

### ForgeSphere

Each run reports its stages and logs to ForgeSphere under the `MICROSERVICE_CLOUDRUN` flow, against the resource id above.
A run needs that id; without it the shared workflow stops before deploying and says so.
