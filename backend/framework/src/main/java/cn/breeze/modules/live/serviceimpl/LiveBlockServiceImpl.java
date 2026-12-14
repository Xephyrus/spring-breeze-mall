package cn.breeze.modules.live.serviceimpl;

import cn.breeze.common.enums.ResultCode;
import cn.breeze.common.exception.ServiceException;
import cn.breeze.common.security.AuthUser;
import cn.breeze.common.security.context.UserContext;
import cn.breeze.common.vo.PageVO;
import cn.breeze.modules.live.entity.dos.LiveBlock;
import cn.breeze.modules.live.entity.dos.LiveRoom;
import cn.breeze.modules.live.repository.LiveRelationRepository;
import cn.breeze.modules.live.service.LiveBlockService;
import cn.breeze.modules.live.service.LiveRoomService;
import cn.breeze.modules.member.entity.dos.Member;
import cn.breeze.modules.member.service.MemberService;
import cn.breeze.mybatis.util.PageUtil;
import com.baomidou.mybatisplus.core.metadata.IPage;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * @author chc
 * @since 2022/6/2114:46
 */
@Service
@RequiredArgsConstructor
public class LiveBlockServiceImpl implements LiveBlockService {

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
        liveRelationRepository.saveOrUpdateBlock(liveBlock);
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
