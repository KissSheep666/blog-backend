package com.kisssheep.backend.service;

import com.kisssheep.backend.common.dto.LoginDto;
import com.kisssheep.backend.common.vo.LoginVo;

public interface AdminService {
    LoginVo login(LoginDto loginDto);
}
