import fs from 'node:fs'
const p = process.argv[2]
let t = fs.readFileSync(p, 'utf8')
const rules = [
  ['public ResultMessage<ImMessage> get(@PathVariable String id) {', 'public ResultMessage<ImMessageVO> get(@PathVariable String id) {'],
  ['return ResultUtil.data(imMessage);', 'return ResultUtil.data(ImConvertMapper.INSTANCE.toImMessageVO(imMessage));'],
  ['public ResultMessage<List<ImMessage>> historyMessage(MessageQueryParams messageQueryParams) {', 'public ResultMessage<List<ImMessageVO>> historyMessage(MessageQueryParams messageQueryParams) {'],
  ['public ResultMessage<ImMessage> save(ImMessage imMessage) {', 'public ResultMessage<ImMessageVO> save(ImMessage imMessage) {'],
  ['public ResultMessage<ImMessage> update(@PathVariable String id, ImMessage imMessage) {', 'public ResultMessage<ImMessageVO> update(@PathVariable String id, ImMessage imMessage) {'],
]
let hit = 0
for (const [from, to] of rules) { if (t.includes(from)) { t = t.split(from).join(to); hit++ } }
for (const imp of ['cn.lili.modules.im.convert.ImConvertMapper', 'cn.lili.modules.im.entity.vo.ImMessageVO']) {
  if (!t.includes('import ' + imp + ';')) t = t.replace(/^import /m, 'import ' + imp + ';\nimport ')
}
fs.writeFileSync(p, t, 'utf8')
console.log('  ✓ ImMessageController (' + hit + '/' + rules.length + ')')
