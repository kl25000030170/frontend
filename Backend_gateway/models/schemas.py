from pydantic import BaseModel

class signupSchema(BaseModel):
    fullname : str
    phone: str
    email: str
    password: str


class signinSchema(BaseModel):
    username:str
    password:str

    