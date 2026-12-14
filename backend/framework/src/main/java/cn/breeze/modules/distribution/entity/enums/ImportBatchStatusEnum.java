package cn.breeze.modules.distribution.entity.enums;

/**
 * 分销员批量导入的批次/明细状态。
 *
 * <p>原先这些状态是散落在实现里的字符串字面量（`"PROCESSING"` / `"SUCCESS"` / `"FAIL"` / `"DONE"`），
 * 拼错不会被编译器发现，只能靠导入功能跑一遍才能看出来。这里枚举化：
 * **枚举名与库里已存的字符串完全一致**，不需要数据迁移。
 *
 * @author Bulbasaur
 * @since 2026-12-12
 */
public enum ImportBatchStatusEnum {
    /**
     * 批次处理中
     */
    PROCESSING,
    /**
     * 明细行导入成功
     */
    SUCCESS,
    /**
     * 明细行导入失败
     */
    FAIL,
    /**
     * 批次处理完成
     */
    DONE,
    /**
     * 批次处理失败（读文件失败、超行数上限等整体性错误）
     */
    FAILED
}
