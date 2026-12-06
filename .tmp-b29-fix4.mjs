import fs from 'node:fs'
const dir = 'backend/framework/src/main/java/cn/lili/modules/member/entity/vo'
fs.writeFileSync(`${dir}/MemberGradeVO.java`, `package cn.lili.modules.member.entity.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.util.Date;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 会员等级视图。
 *
 * @author Bulbasaur
 */
@Data
@NoArgsConstructor
public class MemberGradeVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "ID")
    private String id;

    @Schema(description = "创建时间")
    private Date createTime;

    @Schema(description = "等级名称")
    private String gradeName;

    @Schema(description = "是否默认等级")
    private Boolean isDefault;

    @Schema(description = "等级图片")
    private String gradeImage;

    @Schema(description = "等级背景")
    private String gradeBackground;

    @Schema(description = "等级字体颜色")
    private String gradeFontColor;

    @Schema(description = "所需经验值")
    private Integer requiredExperience;

    @Schema(description = "排序")
    private Integer gradeSort;

    @Schema(description = "状态")
    private String gradeState;

    @Schema(description = "权益ID集合")
    private String benefitIds;
}
`, 'utf8')
console.log('  ✓ MemberGradeVO')

const m = 'backend/framework/src/main/java/cn/lili/modules/member/convert/MemberConvertMapper.java'
let t = fs.readFileSync(m, 'utf8')
if (!t.includes('toMemberGradeVO(')) {
  const lines = t.split(/\r?\n/)
  let last = -1
  for (let i = lines.length - 1; i >= 0; i--) { if (lines[i].trim() === '}') { last = i; break } }
  t = [...lines.slice(0, last),
    '    /**',
    '     * 会员等级实体 → 视图。',
    '     *',
    '     * @param entity 等级实体',
    '     * @return 等级视图',
    '     */',
    '    MemberGradeVO toMemberGradeVO(MemberGrade entity);',
    ...lines.slice(last)].join('\r\n')
  if (!t.includes('import cn.lili.modules.member.entity.vo.MemberGradeVO;')) {
    t = t.replace('import cn.lili.modules.member.entity.vo.MemberGradeDetailVO;', 'import cn.lili.modules.member.entity.vo.MemberGradeDetailVO;\nimport cn.lili.modules.member.entity.vo.MemberGradeVO;')
  }
  fs.writeFileSync(m, t, 'utf8')
  console.log('  ✓ mapper.toMemberGradeVO')
}

// 控制器改用 MemberGradeVO
const c = 'backend/manager-api/src/main/java/cn/lili/controller/manager/member/MemberGradeManagerController.java'
let ct = fs.readFileSync(c, 'utf8')
ct = ct.replace('public ResultMessage<List<MemberGradeDetailVO>> getByPage() {', 'public ResultMessage<List<MemberGradeVO>> getByPage() {')
ct = ct.replace('MemberConvertMapper.INSTANCE::toMemberGradeDetailVO', 'MemberConvertMapper.INSTANCE::toMemberGradeVO')
if (!ct.includes('import cn.lili.modules.member.entity.vo.MemberGradeVO;')) {
  ct = ct.replace(/^import /m, 'import cn.lili.modules.member.entity.vo.MemberGradeVO;\nimport ')
}
fs.writeFileSync(c, ct, 'utf8')
console.log('  ✓ MemberGradeManagerController')
