package cn.breeze.modules.message.repository;

import cn.breeze.modules.message.entity.dos.ShortLink;
import cn.breeze.modules.message.mapper.ShortLinkMapper;
import cn.breeze.mybatis.util.PageUtil;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * 短链接数据访问。
 *
 * <p>约定见 {@code cn.breeze.modules.file.repository.FileRepository}：Wrapper 不出口，
 * 但「按实体属性动态匹配」这种查询在本类内部组装。
 *
 * @author Bulbasaur
 * @since 2026-12-12
 */
@Repository
@RequiredArgsConstructor
public class ShortLinkRepository {

    private final ShortLinkMapper shortLinkMapper;

    /**
     * 按实体上的非空属性动态匹配短链（沿用 {@link PageUtil#initWrapper} 的语义）。
     *
     * @param probe 查询条件载体
     * @return 短链列表
     */
    public List<ShortLink> listMatching(ShortLink probe) {
        return shortLinkMapper.selectList(PageUtil.initWrapper(probe));
    }

    /**
     * 按主键查询。
     *
     * @param id 主键
     * @return 短链（不存在时为空）
     */
    public Optional<ShortLink> findById(String id) {
        return Optional.ofNullable(shortLinkMapper.selectById(id));
    }

    /**
     * 新增短链。
     *
     * @param shortLink 短链
     * @return 是否成功
     */
    public boolean insert(ShortLink shortLink) {
        return shortLinkMapper.insert(shortLink) > 0;
    }
}
