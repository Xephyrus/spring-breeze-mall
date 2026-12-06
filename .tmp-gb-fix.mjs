import fs from 'node:fs'

// 1) mapper：替换 copyGroupBuy
const m = 'backend/framework/src/main/java/cn/lili/modules/promotion/convert/PromotionConvertMapper.java'
let t = fs.readFileSync(m, 'utf8')
t = t.replace('    void copyGroupBuy(GroupBuy groupBuy, @MappingTarget GroupBuyVO target);',
`    GroupBuyVO toGroupBuyVO(GroupBuy groupBuy);

    /**
     * 拼团视图 → 实体（请求入参场景）。
     *
     * @param vo 拼团视图
     * @return 拼团实体
     */
    GroupBuy toGroupBuy(GroupBuyVO vo);`)
fs.writeFileSync(m, t, 'utf8')
console.log('  ✓ mapper')

// 2) service impl
const s = 'backend/framework/src/main/java/cn/lili/modules/promotion/serviceimpl/GroupBuyServiceImpl.java'
let st = fs.readFileSync(s, 'utf8')
st = st.replace('GroupBuyVO groupBuyVO = new GroupBuyVO(groupBuy);', 'GroupBuyVO groupBuyVO = PromotionConvertMapper.INSTANCE.toGroupBuyVO(groupBuy);')
st = st.replace(`                  && promotions instanceof GroupBuyVO) {
              GroupBuyVO groupBuyVO = (GroupBuyVO) promotions;
              this.updateGroupBuyPromotionGoods(groupBuyVO);`,
`                  && promotions.getPromotionGoodsList() != null) {
              this.updateGroupBuyPromotionGoods(promotions);`)
st = st.replace('private void updateGroupBuyPromotionGoods(GroupBuyVO groupBuy) {', 'private void updateGroupBuyPromotionGoods(GroupBuy groupBuy) {')
fs.writeFileSync(s, st, 'utf8')
console.log('  ✓ GroupBuyServiceImpl')
