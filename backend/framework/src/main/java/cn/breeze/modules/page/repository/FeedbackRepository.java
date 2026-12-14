package cn.breeze.modules.page.repository;

import cn.breeze.modules.page.entity.dos.Feedback;
import cn.breeze.modules.page.mapper.FeedbackMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * 意见反馈数据访问。
 *
 * @author Bulbasaur
 * @since 2026-12-14
 */
@Repository
@RequiredArgsConstructor
public class FeedbackRepository {

    private final FeedbackMapper feedbackMapper;

    /**
     * 新增意见反馈。
     *
     * @param feedback 意见反馈
     * @return 是否成功
     */
    public boolean insert(Feedback feedback) {
        return feedbackMapper.insert(feedback) > 0;
    }

    /**
     * 意见反馈分页（无附加条件）。
     *
     * @param page 分页参数
     * @return 分页结果
     */
    public IPage<Feedback> pageAll(IPage<Feedback> page) {
        return feedbackMapper.selectPage(page, null);
    }

    /**
     * 按主键查询意见反馈。
     *
     * @param id 主键
     * @return 意见反馈（不存在时为空）
     */
    public Optional<Feedback> findById(String id) {
        return Optional.ofNullable(feedbackMapper.selectById(id));
    }
}
