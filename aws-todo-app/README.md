# Todo App — AWS Serverless Full-Stack

A full-stack serverless todo application deployed on AWS with automated CI/CD.

## Architecture

```
                    ┌─────────────────────────────────────────────┐
                    │              GitHub Actions                   │
                    │  push to main → build → test → deploy        │
                    └───────────────────┬─────────────────────────┘
                                        │
              ┌─────────────────────────▼──────────────────────────┐
              │                      AWS                            │
              │                                                      │
              │  ┌──────────┐    ┌───────────┐    ┌─────────────┐  │
User ────────►│  │CloudFront│    │API Gateway│    │   Lambda    │  │
              │  │  (CDN)   │    │ (HTTP API)│───►│  (Java 17)  │  │
              │  └────┬─────┘    └─────┬─────┘    └──────┬──────┘  │
              │       │                │                  │          │
              │  ┌────▼─────┐         │           ┌──────▼──────┐  │
              │  │    S3    │         │           │  DynamoDB   │  │
              │  │(React UI)│         │           │  (NoSQL DB) │  │
              │  └──────────┘         │           └─────────────┘  │
              │                       │                              │
              │                  CloudWatch                          │
              │                  (Logs + Alerts)                     │
              └─────────────────────────────────────────────────────┘
```

## Tech Stack

| Layer | Technology |
|---|---|
| Frontend | React 18 + Vite |
| Backend | Java 17 + AWS Lambda |
| Database | DynamoDB (serverless) |
| API | API Gateway HTTP API |
| CDN | CloudFront + S3 |
| IaC | Terraform |
| CI/CD | GitHub Actions |
| Monitoring | CloudWatch |

## Project Structure

```
aws-todo-app/
├── .github/workflows/
│   └── deploy.yml          # CI/CD pipeline
├── backend/
│   ├── src/main/java/com/todo/
│   │   ├── handler/        # Lambda request handler
│   │   ├── model/          # Todo data model
│   │   └── repository/     # DynamoDB access layer
│   └── pom.xml
├── frontend/
│   ├── src/
│   │   ├── App.jsx
│   │   └── main.jsx
│   ├── index.html
│   └── package.json
└── terraform/
    └── main.tf             # All AWS infrastructure
```

## Prerequisites

- AWS CLI configured (`aws configure`)
- Terraform >= 1.5.0
- Java 17 + Maven
- Node.js 20+

## Local Development

### Backend
```bash
cd backend
mvn clean package
# Test locally with AWS SAM (optional)
sam local start-api
```

### Frontend
```bash
cd frontend
npm install
npm run dev
```

## Deployment

### First-time setup

1. **Build the backend JAR:**
   ```bash
   cd backend && mvn clean package
   ```

2. **Deploy infrastructure:**
   ```bash
   cd terraform
   terraform init
   terraform apply
   ```

3. **Set the API URL in your frontend env:**
   ```bash
   # Copy the API URL from terraform output
   echo "VITE_API_URL=https://your-api-id.execute-api.us-east-1.amazonaws.com" > frontend/.env
   ```

4. **Build and deploy frontend:**
   ```bash
   cd frontend && npm run build
   aws s3 sync dist/ s3://your-bucket-name/
   ```

### Automated (via GitHub Actions)

Set these secrets in your GitHub repository:
- `AWS_ACCESS_KEY_ID`
- `AWS_SECRET_ACCESS_KEY`
- `API_URL` — from `terraform output api_url`

Every push to `main` automatically builds, tests, and deploys.

## API Endpoints

| Method | Path | Description |
|---|---|---|
| GET | /todos | List all todos |
| GET | /todos/{id} | Get a todo |
| POST | /todos | Create a todo |
| PUT | /todos/{id} | Update a todo |
| DELETE | /todos/{id} | Delete a todo |

## Cost Estimate

This project runs well within the AWS free tier:
- Lambda: 1M requests/month free
- DynamoDB: 25 GB storage + 25 WCU/RCU free
- API Gateway: 1M calls/month free
- CloudFront: 1 TB data transfer free
- S3: 5 GB storage free

**Estimated cost after free tier: ~$0–2/month** for low traffic.
