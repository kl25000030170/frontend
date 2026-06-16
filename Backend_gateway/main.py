from fastapi import FastAPI, Request, Response
from fastapi.middleware.cors import CORSMiddleware
import httpx

app = FastAPI()

origins = ["http://localhost:5173", "https://localhost:5173"]

app.add_middleware(
    CORSMiddleware,
    allow_origins = origins,
    allow_credentials = True,
    allow_methods = ["*"],
    allow_headers = ["*"]
)

AUTH_SERVICE_URL = "http://localhost:9090"
TASK_SERVICE_URL = "http://localhost:8002"

async def proxy_request(request: Request, target_url: str, path: str):
    url = f"{target_url}/{path}"
    
    # Read body
    body = await request.body()
    
    # Copy headers and remove host header
    headers = dict(request.headers)
    headers.pop("host", None)
    
    # Keep query parameters
    params = dict(request.query_params)
    
    async with httpx.AsyncClient() as client:
        try:
            resp = await client.request(
                method=request.method,
                url=url,
                headers=headers,
                params=params,
                content=body,
                timeout=60.0
            )
            
            # Forward headers (exclude transfer-encoding and content-length)
            response_headers = dict(resp.headers)
            response_headers.pop("transfer-encoding", None)
            response_headers.pop("content-length", None)
            
            return Response(
                content=resp.content,
                status_code=resp.status_code,
                headers=response_headers
            )
        except httpx.RequestError as exc:
            return Response(
                content=f"Gateway routing error: {exc}",
                status_code=502
            )

@app.api_route("/authservice/{path:path}", methods=["GET", "POST", "PUT", "DELETE", "OPTIONS", "PATCH"])
async def auth_proxy(request: Request, path: str):
    return await proxy_request(request, AUTH_SERVICE_URL, f"authservice/{path}")

@app.api_route("/task/{path:path}", methods=["GET", "POST", "PUT", "DELETE", "OPTIONS", "PATCH"])
async def task_proxy(request: Request, path: str):
    return await proxy_request(request, TASK_SERVICE_URL, f"task/{path}")

@app.get("/")
def home():
    return "Server started"

