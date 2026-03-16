package com.fresh.service;

import com.fresh.dto.req.LoginReq;
import com.fresh.dto.req.RegisterReq;
import com.fresh.dto.resp.LoginResp;

public interface AuthService {
    LoginResp userLogin(LoginReq req);
    LoginResp merchantLogin(LoginReq req);
    LoginResp adminLogin(LoginReq req);
    void userRegister(RegisterReq req);
    void merchantRegister(RegisterReq req);
}
