package cn.breeze.modules.im.serviceimpl;

import cn.breeze.cache.Cache;
import cn.breeze.common.enums.ResultCode;
import cn.breeze.common.exception.ServiceException;
import cn.breeze.common.security.token.Token;
import cn.breeze.common.utils.StringUtils;
import cn.breeze.modules.im.convert.ImConvertMapper;
import cn.breeze.modules.im.entity.dos.Seat;
import cn.breeze.modules.im.entity.enums.OnlineStatusEnum;
import cn.breeze.modules.im.entity.vo.SeatVO;
import cn.breeze.modules.im.repository.SeatRepository;
import cn.breeze.modules.im.service.SeatService;
import cn.breeze.modules.im.token.SeatTokenGenerate;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 坐席业务层实现
 *
 * @author pikachu
 * @since 2020-02-18 16:18:56
 */
@Service
@Transactional(rollbackFor = Exception.class)
@RequiredArgsConstructor
public class SeatServiceImpl implements SeatService {

    private final SeatTokenGenerate seatTokenGenerate;

    private final Cache<Object> cache;

    private final SeatRepository seatRepository;

    /**
     * 快捷登录缓存前缀
     */
    private static String prefix = "{quick_login}_";

    @Override
    public List<SeatVO> seatVoList(String storeId) {

        List<Seat> list = seatRepository.listByTenantId(storeId);

        // 转换模型为VO
        // 原来这里是 (SeatVO) item 强转：Seat 实例不是 SeatVO，必然 ClassCastException，改成显式映射
        List<SeatVO> results =
                list.stream().map(ImConvertMapper.INSTANCE::toSeatVO).collect(Collectors.toList());
        // 填充坐席当前状态
        // todo
        results.forEach(item -> {
            item.setOnlineStatus(OnlineStatusEnum.ONLINE.name());
        });
        return results;
    }

    @Override
    public Token usernameLogin(String username, String password) {

        Seat seat = this.findByUsername(username);
        // 判断用户是否存在、是否被禁用
        // 原实现写的是 !seat.getDisabled()：**禁用状态反而能登录、正常坐席却被拒绝**
        if (seat == null || Boolean.TRUE.equals(seat.getDisabled())) {
            throw new ServiceException(ResultCode.ERROR);
        }
        // 判断密码是否输入正确
        if (!new BCryptPasswordEncoder().matches(password, seat.getPassword())) {
            throw new ServiceException(ResultCode.ERROR);
        }
        return seatTokenGenerate.createToken(seat, true);
    }

    @Override
    public String createQuickLoginCode(String username) {
        String code = UUID.randomUUID().toString();
        cache.put(prefix + code, username, 20L);
        return code;
    }

    @Override
    public Token quickLogin(String code) {
        String username = cache.get(prefix + code);
        cache.remove(prefix + code);
        if (StringUtils.isEmpty(username)) {
            throw new ServiceException(ResultCode.ERROR);
        }
        return seatTokenGenerate.createToken(findByUsername(username), true);
    }

    /**
     * 查询坐席
     *
     * @param username
     * @return
     */
    @Override
    public Seat findByUsername(String username) {
        return seatRepository.findByUsername(username).orElse(null);
    }
}
