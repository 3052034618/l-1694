package com.travel.platform.service;

import com.travel.platform.dto.LoginDTO;
import com.travel.platform.dto.RegisterDTO;
import com.travel.platform.vo.LoginVO;

public interface AuthService {

    LoginVO login(LoginDTO loginDTO);

    void register(RegisterDTO registerDTO);

    void logout();
}
