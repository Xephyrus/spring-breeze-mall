package cn.breeze.modules.message.service;

import cn.breeze.modules.message.entity.dos.ShortLink;
import java.util.List;

/**
 * 短链接 业务层
 *
 * @author Chopper
 */
public interface ShortLinkService {

    /**
     * 按主键查询。
     *
     * @param id 主键
     * @return 短链，不存在时返回 null
     */
    ShortLink getById(String id);

    /**
     * 新增短链。
     *
     * @param shortLink 短链
     * @return 是否成功
     */
    boolean save(ShortLink shortLink);

    /**
     * 根据模型，查询返回的集合
     *
     * @param shortLink 短链接模型
     * @return 端链接集合
     */
    List<ShortLink> queryShortLinks(ShortLink shortLink);
}
