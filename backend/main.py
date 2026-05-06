from fastapi import FastAPI
from fastapi.middleware.cors import CORSMiddleware

from backend.database import init_db
from backend.routers import events, analysis

app = FastAPI(
    title="Samsung Network Diagnostics API",
    description="Receives call drop and setup failure logs from the Samsung Network Diagnostics app and provides root-cause analysis.",
    version="1.0.0"
)

app.add_middleware(
    CORSMiddleware,
    allow_origins=["*"],
    allow_methods=["*"],
    allow_headers=["*"],
)

app.include_router(events.router, prefix="/api/v1", tags=["events"])
app.include_router(analysis.router, prefix="/api/v1", tags=["analysis"])


@app.on_event("startup")
def on_startup():
    init_db()


@app.get("/health")
def health():
    return {"status": "ok"}
