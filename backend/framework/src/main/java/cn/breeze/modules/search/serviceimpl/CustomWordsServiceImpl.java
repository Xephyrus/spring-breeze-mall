package cn.breeze.modules.search.serviceimpl;

import cn.breeze.common.context.ThreadContextHolder;
import cn.breeze.common.enums.ResultCode;
import cn.breeze.common.exception.ServiceException;
import cn.breeze.common.vo.PageVO;
import cn.breeze.modules.search.convert.SearchConvertMapper;
import cn.breeze.modules.search.entity.dos.CustomWords;
import cn.breeze.modules.search.entity.vo.CustomWordsVO;
import cn.breeze.modules.search.repository.CustomWordsRepository;
import cn.breeze.modules.search.repository.SearchWordRepository;
import cn.breeze.modules.search.service.CustomWordsService;
import cn.breeze.mybatis.util.PageUtil;
import com.baomidou.mybatisplus.core.metadata.IPage;
import jakarta.servlet.http.HttpServletResponse;
import java.nio.charset.StandardCharsets;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 自定义分词业务层实现。
 *
 * <p>不再继承 {@code ServiceImpl}：CRUD 由 {@link CustomWordsRepository} 收口。
 *
 * @author paulG
 * @since 2020/10/15
 **/
@Slf4j
@Service
@RequiredArgsConstructor
public class CustomWordsServiceImpl implements CustomWordsService {

    private final SearchWordRepository searchWordRepository;

    private final CustomWordsRepository customWordsRepository;

    @Override
    public String deploy() {
        List<CustomWords> list = searchWordRepository.listEnabled(1);

        HttpServletResponse response = ThreadContextHolder.getHttpResponse();
        StringBuilder builder = new StringBuilder();
        if (list != null && !list.isEmpty()) {
            boolean flag = true;
            for (CustomWords customWords : list) {
                if (flag) {
                    try {
                        response.setHeader(
                                "Last-Modified", customWords.getCreateTime().toString());
                        response.setHeader("ETag", Integer.toString(list.size()));
                    } catch (Exception e) {
                        log.error("自定义分词错误", e);
                    }
                    builder.append(customWords.getName());
                    flag = false;
                } else {
                    builder.append("\n");
                    builder.append(customWords.getName());
                }
            }
        }

        return new String(builder.toString().getBytes(StandardCharsets.UTF_8));
    }

    /**
     * 添加自定义分词
     *
     * @param customWordsVO 自定义分词信息
     * @return 是否添加成功
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean addCustomWords(CustomWordsVO customWordsVO) {
        CustomWords one =
                searchWordRepository.findByName(customWordsVO.getName()).orElse(null);
        if (one != null && one.getDisabled().equals(1)) {
            return false;
        } else if (one != null && !one.getDisabled().equals(1)) {
            searchWordRepository.deleteByName(customWordsVO.getName());
        }
        customWordsVO.setDisabled(1);
        return customWordsRepository.insert(SearchConvertMapper.INSTANCE.toCustomWords(customWordsVO));
    }

    /**
     * 删除自定义分词
     *
     * @param id 自定义分词id
     * @return 是否删除成功
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteCustomWords(String id) {
        if (customWordsRepository.findById(id).isEmpty()) {
            throw new ServiceException(ResultCode.CUSTOM_WORDS_NOT_EXIST_ERROR);
        }
        return customWordsRepository.deleteById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteBathByName(List<String> names) {
        return searchWordRepository.deleteByNames(names) > 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public long insertBatchCustomWords(List<CustomWords> customWordsList) {
        return customWordsRepository.insertIgnoreBatch(customWordsList);
    }

    /**
     * 修改自定义分词
     *
     * @param customWordsVO 自定义分词信息
     * @return 是否修改成功
     */
    @Override
    public boolean updateCustomWords(CustomWordsVO customWordsVO) {
        if (customWordsRepository.findById(customWordsVO.getId()).isEmpty()) {
            throw new ServiceException(ResultCode.CUSTOM_WORDS_NOT_EXIST_ERROR);
        }
        return customWordsRepository.updateById(SearchConvertMapper.INSTANCE.toCustomWords(customWordsVO));
    }

    /**
     * 分页查询自定义分词
     *
     * @param words  分词
     * @param pageVo 分页信息
     * @return 自定义分词分页信息
     */
    @Override
    public IPage<CustomWords> getCustomWordsByPage(String words, PageVO pageVo) {
        return searchWordRepository.pageByNameLike(PageUtil.initPage(pageVo), words);
    }

    @Override
    public boolean existWords(String words) {
        return searchWordRepository.existsByName(words);
    }
}
