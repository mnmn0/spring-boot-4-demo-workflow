-- Spring Modulith 2.0.5 (JDBC events) の V2 スキーマに合わせて不足カラムを追加する。
-- V15 は CREATE TABLE IF NOT EXISTS のため、古い Modulith（V1 スキーマの 6 カラム）で作成されたテーブルが
-- testcontainers の再利用機構や開発環境に残っている場合、SELECT 時に BadSqlGrammarException が起きる。
-- 本マイグレーションは冪等で、新規構築済みの 9 カラム環境では何も変更しない。

ALTER TABLE event_publication
    ADD COLUMN IF NOT EXISTS status                 TEXT,
    ADD COLUMN IF NOT EXISTS completion_attempts    INT,
    ADD COLUMN IF NOT EXISTS last_resubmission_date TIMESTAMP WITH TIME ZONE;
