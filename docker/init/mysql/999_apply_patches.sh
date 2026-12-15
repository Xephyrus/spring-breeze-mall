#!/usr/bin/env bash
set -e

# 停止自动执行历史 patches/*.sql（2026-12-15 对账结论，详见 backend/DB/PATCH-RECONCILIATION.md）：
#
# 1. MySQL entrypoint 按 glob 顺序执行文件，本脚本排在 breeze.sql 之前；
#    但 2026-07-23-distribution-v2.sql 等并不是「表不存在也安全」的补丁，空库会在
#    ALTER TABLE breeze_distribution 时报 ERROR 1146，直接让全新 compose 初始化失败。
# 2. 当前 breeze.sql 已包含历史 patches 的最终结构/种子，随后 Flyway 会以 V2 为 baseline
#    补跑 V3–V22；全新空库路径则由 Flyway 直接跑 V1–V22。
# 3. patches/ 保留为存量库手工升级参考，不再在新库初始化时自动执行。
#
# 请勿在 Docker init 里恢复这个循环；新增结构变化一律写 Flyway 迁移。
echo "[mysql-init] historical patches/*.sql are not auto-applied; Flyway owns migrations."
