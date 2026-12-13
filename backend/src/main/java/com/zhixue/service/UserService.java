package com.zhixue.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.zhixue.common.BizException;
import com.zhixue.common.ErrorCode;
import com.zhixue.dto.auth.UserVO;
import com.zhixue.dto.user.ChangePasswordRequest;
import com.zhixue.dto.user.UpdateProfileRequest;
import com.zhixue.dto.user.UserMeVO;
import com.zhixue.entity.LearningProgress;
import com.zhixue.entity.User;
import com.zhixue.entity.vo.PracticeStatsVO;
import com.zhixue.mapper.LearningProgressMapper;
import com.zhixue.mapper.PracticeRecordMapper;
import com.zhixue.mapper.UserMapper;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

/**
 * 用户服务：个人资料读写、学习统计、修改密码。
 */
@Service
public class UserService {

    private final UserMapper userMapper;
    private final LearningProgressMapper learningProgressMapper;
    private final PracticeRecordMapper practiceRecordMapper;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public UserService(UserMapper userMapper,
                       LearningProgressMapper learningProgressMapper,
                       PracticeRecordMapper practiceRecordMapper) {
        this.userMapper = userMapper;
        this.learningProgressMapper = learningProgressMapper;
        this.practiceRecordMapper = practiceRecordMapper;
    }

    public UserMeVO getMe(Long userId) {
        User user = requireUser(userId);
        UserMeVO vo = new UserMeVO();
        vo.setId(user.getId());
        vo.setUsername(user.getUsername());
        vo.setNickname(user.getNickname());
        vo.setEmail(user.getEmail());
        vo.setAvatar(user.getAvatar());
        vo.setDirection(user.getDirection());
        vo.setGoal(user.getGoal());

        Long learned = learningProgressMapper.selectCount(new LambdaQueryWrapper<LearningProgress>()
                .eq(LearningProgress::getUserId, userId)
                .gt(LearningProgress::getProgress, 0));
        vo.setLearnedKpCount(learned == null ? 0 : learned);

        vo.setDoneQuestionCount(practiceRecordMapper.countDistinctQuestion(userId));

        PracticeStatsVO stats = practiceRecordMapper.selectStats(userId);
        vo.setCorrectRate(stats != null && stats.getCorrectRate() != null
                ? stats.getCorrectRate().doubleValue() / 100.0 : 0.0);
        return vo;
    }

    public UserVO updateProfile(Long userId, UpdateProfileRequest req) {
        User user = requireUser(userId);
        if (req.getNickname() != null) {
            user.setNickname(req.getNickname());
        }
        if (req.getEmail() != null) {
            user.setEmail(req.getEmail());
        }
        if (req.getDirection() != null) {
            user.setDirection(req.getDirection());
        }
        if (req.getGoal() != null) {
            user.setGoal(req.getGoal());
        }
        if (req.getAvatar() != null) {
            user.setAvatar(req.getAvatar());
        }
        userMapper.updateById(user);
        return toUserVO(user);
    }

    public void changePassword(Long userId, ChangePasswordRequest req) {
        User user = requireUser(userId);
        if (!passwordEncoder.matches(req.getOldPassword(), user.getPassword())) {
            throw new BizException(ErrorCode.PASSWORD_WRONG);
        }
        user.setPassword(passwordEncoder.encode(req.getNewPassword()));
        userMapper.updateById(user);
    }

    private User requireUser(Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BizException(ErrorCode.UNAUTHORIZED);
        }
        return user;
    }

    private UserVO toUserVO(User user) {
        UserVO vo = new UserVO();
        vo.setId(user.getId());
        vo.setUsername(user.getUsername());
        vo.setNickname(user.getNickname());
        vo.setEmail(user.getEmail());
        vo.setAvatar(user.getAvatar());
        vo.setDirection(user.getDirection());
        vo.setGoal(user.getGoal());
        return vo;
    }
}
