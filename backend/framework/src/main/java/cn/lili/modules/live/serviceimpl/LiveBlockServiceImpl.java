package cn.lili.modules.live.serviceimpl;

import cn.lili.common.enums.ResultCode;
import cn.lili.common.exception.ServiceException;
import cn.lili.common.security.AuthUser;
import cn.lili.common.security.context.UserContext;
import cn.lili.common.vo.PageVO;
import cn.lili.modules.live.entity.dos.LiveBlock;
import cn.lili.modules.live.entity.dos.LiveRoom;
import cn.lili.modules.live.mapper.LiveBlockMapper;
import cn.lili.modules.live.repository.LiveRelationRepository;
import cn.lili.modules.live.service.LiveBlockService;
import cn.lili.modules.live.service.LiveRoomService;
import cn.lili.modules.member.entity.dos.Member;
import cn.lili.modules.member.service.MemberService;
import cn.lili.mybatis.util.PageUtil;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * @author chc
 * @since 2022/6/2114:46
 */
@Service
@RequiredArgsConstructor
public class LiveBlockServiceImpl extends ServiceImpl<LiveBlockMapper, LiveBlock> implements LiveBlockService {

    private final MemberService memberService;

    private final LiveRoomService liveRoomService;

    private final LiveRelationRepository liveRelationRepository;

    @Override
    public List<LiveBlock> liveBlockList() {
        AuthUser currentUser = UserContext.getCurrentUser();
        if (currentUser == null) {
            throw new ServiceException(ResultCode.USER_NOT_LOGIN);
        }
        return liveRelationRepository.listBlocksByStoreId(currentUser.getStoreId());
    }

    @Override
    public IPage<LiveBlock> liveBlockPage(PageVO page) {
        AuthUser currentUser = UserContext.getCurrentUser();
        if (currentUser == null) {
            throw new ServiceException(ResultCode.USER_NOT_LOGIN);
        }
        return liveRelationRepository.pageBlocksByStoreId(PageUtil.initPage(page), currentUser.getStoreId());
    }

    @Override
    public void blockUser(String memberId, String liveRoomId, String reason) {
        Member member = memberService.getById(memberId);
        if (member == null) {
            throw new ServiceException(ResultCode.USER_NOT_EXIST);
        }
        LiveRoom liveRoom = liveRoomService.getById(liveRoomId);
        if (liveRoom == null) {
            throw new ServiceException(ResultCode.LIVE_ROOM_NOT_EXIST);
        }
        LiveBlock liveBlock = new LiveBlock();
        liveBlock.setUserId(memberId);
        liveBlock.setUserName(member.getNickName());
        liveBlock.setUserAvatar(member.getFace());
        liveBlock.setLiveRoomId(liveRoomId);
        liveBlock.setStoreId(liveRoom.getStoreId());
        liveBlock.setStoreName(liveRoom.getStoreName());
        liveBlock.setReason(reason);
        this.saveOrUpdate(liveBlock);
    }

    @Override
    public void unblockUser(String userId, String liveRoomId) {
        LiveRoom liveRoom = liveRoomService.getById(liveRoomId);
        if (liveRoom == null) {
            throw new ServiceException(ResultCode.LIVE_ROOM_NOT_EXIST);
        }
        liveRelationRepository.deleteBlockByUserAndStore(userId, liveRoom.getStoreId());
    }
}
