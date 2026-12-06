import fs from 'node:fs'
const p = 'backend/architecture-tests/src/test/java/cn/lili/architecture/ArchitectureTest.java'
let t = fs.readFileSync(p, 'utf8')
t = t.replace(`static final ArchRule voMustNotExtendPersistenceEntity = FreezingArchRule.freeze(classes()`,
  `static final ArchRule voMustNotExtendPersistenceEntity = classes()`)
t = t.replace(`.because("VO/DTO 继承实体会把实体字段（含后续新增的敏感字段）无条件带进接口响应；出参请显式列字段"));`,
  `.because("VO/DTO 继承实体会把实体字段（含后续新增的敏感字段）无条件带进接口响应；出参请显式列字段");`)
fs.writeFileSync(p, t, 'utf8')
console.log('  ✓ 规则去冻结（硬规则）')
