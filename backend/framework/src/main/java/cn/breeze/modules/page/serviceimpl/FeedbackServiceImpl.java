package cn.breeze.modules.page.serviceimpl;

import cn.breeze.modules.page.entity.dos.Feedback;
import cn.breeze.modules.page.repository.FeedbackRepository;
import cn.breeze.modules.page.service.FeedbackService;
import com.baomidou.mybatisplus.core.metadata.IPage;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * 意见反馈业务层实现
 *
 * @author Chopper
 * @since 2020/11/18 11:40 上午
 */
@Service
@RequiredArgsConstructor
public class FeedbackServiceImpl implements FeedbackService {

    private final FeedbackRepository feedbackRepository;

    @Override
    public boolean save(Feedback feedback) {
        return feedbackRepository.insert(feedback);
    }

    @Override
    public IPage<Feedback> page(IPage<Feedback> page) {
        return feedbackRepository.pageAll(page);
    }

    @Override
    public Feedback getById(String id) {
        return feedbackRepository.findById(id).orElse(null);
    }
}
