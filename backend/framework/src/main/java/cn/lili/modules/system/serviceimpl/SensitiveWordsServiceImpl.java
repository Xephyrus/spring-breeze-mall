package cn.lili.modules.system.serviceimpl;

import cn.lili.cache.Cache;
import cn.lili.cache.CachePrefix;
import cn.lili.modules.system.entity.dos.SensitiveWords;
import cn.lili.modules.system.repository.SensitiveWordsRepository;
import cn.lili.modules.system.service.SensitiveWordsService;
import com.baomidou.mybatisplus.core.metadata.IPage;
import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * 敏感词业务层实现。
 *
 * <p>不再继承 {@code ServiceImpl}：读写在 {@link SensitiveWordsRepository}，
 * 缓存刷新留在业务层（它依赖 {@link Cache} 语义）。
 *
 * @author Bulbasaur
 * @since 2020/11/17 8:02 下午
 */
@Service
@RequiredArgsConstructor
public class SensitiveWordsServiceImpl implements SensitiveWordsService {

    private final Cache<Object> cache;

    private final SensitiveWordsRepository sensitiveWordsRepository;

    @Override
    public List<SensitiveWords> list() {
        return sensitiveWordsRepository.listAll();
    }

    @Override
    public IPage<SensitiveWords> page(IPage<SensitiveWords> page) {
        return sensitiveWordsRepository.page(page);
    }

    @Override
    public SensitiveWords getById(String id) {
        return sensitiveWordsRepository.findById(id).orElse(null);
    }

    @Override
    public boolean save(SensitiveWords sensitiveWords) {
        return sensitiveWordsRepository.insert(sensitiveWords);
    }

    @Override
    public boolean updateById(SensitiveWords sensitiveWords) {
        return sensitiveWordsRepository.updateById(sensitiveWords);
    }

    @Override
    public boolean removeByIds(Collection<String> ids) {
        return sensitiveWordsRepository.deleteByIds(ids) > 0;
    }

    @Override
    public void resetCache() {
        List<SensitiveWords> sensitiveWordsList = sensitiveWordsRepository.listAll();

        if (sensitiveWordsList == null || sensitiveWordsList.isEmpty()) {
            return;
        }
        List<String> sensitiveWords = sensitiveWordsList.stream()
                .map(SensitiveWords::getSensitiveWord)
                .collect(Collectors.toList());
        cache.put(CachePrefix.SENSITIVE.getPrefix(), sensitiveWords);
    }
}
