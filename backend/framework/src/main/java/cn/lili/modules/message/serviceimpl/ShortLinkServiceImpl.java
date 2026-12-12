package cn.lili.modules.message.serviceimpl;

import cn.lili.modules.message.entity.dos.ShortLink;
import cn.lili.modules.message.repository.ShortLinkRepository;
import cn.lili.modules.message.service.ShortLinkService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * 短链接业务实现。
 *
 * <p>不再继承 {@code ServiceImpl}：查询与新增由 {@link ShortLinkRepository} 收口。
 *
 * @author Chopper
 */
@Service
@RequiredArgsConstructor
public class ShortLinkServiceImpl implements ShortLinkService {

    private final ShortLinkRepository shortLinkRepository;

    @Override
    public List<ShortLink> queryShortLinks(ShortLink shortLink) {
        return shortLinkRepository.listMatching(shortLink);
    }

    @Override
    public ShortLink getById(String id) {
        return shortLinkRepository.findById(id).orElse(null);
    }

    @Override
    public boolean save(ShortLink shortLink) {
        return shortLinkRepository.insert(shortLink);
    }
}
