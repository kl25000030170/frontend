from fastapi import APIRouter
from models.schemas import signinSchema ,signupSchema

router = APIRouter(prefix="/authservice")

@router.post("/signup")
async def signupSchema(U:signupSchema):
  return{
    "code" : 209,
    "message" : U
  }

@router.post("/signin")
async def signinSchema(U:signinSchema):
  return{
    "code" : 209,
    "message" : U
  }