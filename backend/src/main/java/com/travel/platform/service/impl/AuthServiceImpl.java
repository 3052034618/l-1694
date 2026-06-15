package com.travel.platform.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.travel.platform.common.ResultCode;
import com.travel.platform.dto.LoginDTO;
import com.travel.platform.dto.RegisterDTO;
import com.travel.platform.entity.AgencyInfo;
import com.travel.platform.entity.GuideInfo;
import com.travel.platform.entity.SysUser;
import com.travel.platform.entity.TouristInfo;
import com.travel.platform.exception.BusinessException;
import com.travel.platform.mapper.AgencyInfoMapper;
import com.travel.platform.mapper.GuideInfoMapper;
import com.travel.platform.mapper.SysUserMapper;
import com.travel.platform.mapper.TouristInfoMapper;
import com.travel.platform.service.AuthService;
import com.travel.platform.utils.JwtUtil;
import com.travel.platform.vo.LoginVO;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final SysUserMapper sysUserMapper;
    private final TouristInfoMapper touristInfoMapper;
    private final GuideInfoMapper guideInfoMapper;
    private final AgencyInfoMapper agencyInfoMapper;
    private final JwtUtil jwtUtil;
    private final PasswordEncoder passwordEncoder;

    @Override
    public LoginVO login(LoginDTO loginDTO) {
        LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysUser::getUsername, loginDTO.getUsername());
        SysUser user = sysUserMapper.selectOne(wrapper);

        if (user == null) {
            throw new BusinessException(ResultCode.USER_NOT_EXIST);
        }

        if (user.getStatus() == 0) {
            throw new BusinessException(ResultCode.USER_DISABLED);
        }

        if (!passwordEncoder.matches(loginDTO.getPassword(), user.getPassword())) {
            throw new BusinessException(ResultCode.LOGIN_ERROR);
        }

        String token = jwtUtil.generateToken(user.getId(), user.getUsername(), user.getRole());

        LoginVO loginVO = new LoginVO();
        loginVO.setToken(token);
        loginVO.setUserId(user.getId());
        loginVO.setUsername(user.getUsername());
        loginVO.setRealName(user.getRealName());
        loginVO.setRole(user.getRole());
        loginVO.setAvatar(user.getAvatar());

        return loginVO;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void register(RegisterDTO registerDTO) {
        LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysUser::getUsername, registerDTO.getUsername());
        Long count = sysUserMapper.selectCount(wrapper);
        if (count > 0) {
            throw new BusinessException(ResultCode.USER_ALREADY_EXIST);
        }

        SysUser user = new SysUser();
        user.setUsername(registerDTO.getUsername());
        user.setPassword(passwordEncoder.encode(registerDTO.getPassword()));
        user.setRealName(registerDTO.getRealName());
        user.setPhone(registerDTO.getPhone());
        user.setEmail(registerDTO.getEmail());
        user.setRole(registerDTO.getRole());
        user.setStatus(1);
        user.setCreateTime(LocalDateTime.now());
        user.setUpdateTime(LocalDateTime.now());
        sysUserMapper.insert(user);

        switch (registerDTO.getRole()) {
            case "TOURIST":
                TouristInfo touristInfo = new TouristInfo();
                touristInfo.setUserId(user.getId());
                touristInfo.setCreateTime(LocalDateTime.now());
                touristInfo.setUpdateTime(LocalDateTime.now());
                touristInfoMapper.insert(touristInfo);
                break;
            case "GUIDE":
                GuideInfo guideInfo = new GuideInfo();
                guideInfo.setUserId(user.getId());
                guideInfo.setStatus(1);
                guideInfo.setCurrentLoad(0);
                guideInfo.setMaxLoad(3);
                guideInfo.setTotalTours(0);
                guideInfo.setCreateTime(LocalDateTime.now());
                guideInfo.setUpdateTime(LocalDateTime.now());
                guideInfoMapper.insert(guideInfo);
                break;
            case "AGENCY":
                AgencyInfo agencyInfo = new AgencyInfo();
                agencyInfo.setUserId(user.getId());
                agencyInfo.setStatus(1);
                agencyInfo.setTotalOrders(0);
                agencyInfo.setCreateTime(LocalDateTime.now());
                agencyInfo.setUpdateTime(LocalDateTime.now());
                agencyInfoMapper.insert(agencyInfo);
                break;
            default:
                break;
        }
    }

    @Override
    public void logout() {
    }
}
