package cn.breeze.modules.page.service;

import cn.breeze.modules.page.entity.dos.Feedback;
import com.baomidou.mybatisplus.core.metadata.IPage;

/**
 * 意见反馈业务层
 *
 * @author pikachu
 * @since 2020/11/18 11:40 上午
 */
public interface FeedbackService {

    /**
     * 新增意见反馈。
     *
     * @param feedback 意见反馈
     * @return 是否成功
     */
    boolean save(Feedback feedback);

    /**
     * 分页查询意见反馈。
     *
     * @param page 分页参数
     * @return 分页结果
     */
    IPage<Feedback> page(IPage<Feedback> page);

    /**
     * 按主键查询意见反馈。
     *
     * @param id 主键
     * @return 意见反馈，不存在时返回 null
     */
    Feedback getById(String id);
}
