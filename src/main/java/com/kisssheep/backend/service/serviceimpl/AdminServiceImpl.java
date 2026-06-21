package com.kisssheep.backend.service.serviceimpl;


import com.kisssheep.backend.common.Result;
import com.kisssheep.backend.common.dto.LoginDto;
import com.kisssheep.backend.common.exception.BadRequestException;
import com.kisssheep.backend.common.security.JwtTokenProvider;
import com.kisssheep.backend.common.vo.LoginVo;
import com.kisssheep.backend.common.vo.PostVo;
import com.kisssheep.backend.service.AdminService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AdminServiceImpl implements AdminService {

    //从系统变量里 获得管理员用户名和密码
    @Value("${system.admin.username}")
    private String adminUsername;

    @Value("${system.admin.password}")
    private String adminPassword;

    //完成跟token相关的操作 如何生成 验证等操作
    @Autowired
    private JwtTokenProvider jwtTokenProvider;

    //密码的加密类
    @Autowired
    private PasswordEncoder passwordEncoder;







    /**
     * 管理员登录 需要和配置文件中的用户名 和 密码 进行比对 不用再通过数据库了
     * 这里的操作细节 得到密码 加密比较 返回token 而另一个过滤类 是在发送请求是携带的 对token解析之类的的逻辑
     * 对用户的操作同理 得到用户给出的账号密码 -> 在数据库中进行比对(借助passwordEncoder类 进行加密后的比对 ) 返回一个token 在后续的过滤类中进行比较
     * @param loginDto
     * @return
     */
    //登录的流程
    @Override
    public LoginVo login(LoginDto loginDto) {
        //业务逻辑 检查用户名和用户的密码
        String username = loginDto.getUsername();
        String password = loginDto.getPassword();
        //调用工具类进行用户名和密码的校验 自动对其进行了加密后的比较
        if (!username.equals(adminUsername) || !passwordEncoder.matches(password, adminPassword)){
            throw new BadRequestException("用户名或密码错误");
        }
        //比对通过,生成token
        String token = jwtTokenProvider.generateToken(username);
        return new LoginVo(token);
    }


}
