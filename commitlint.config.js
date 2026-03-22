module.exports = {
  extends: ['@commitlint/config-conventional'],
  rules: {
    // 日本語メッセージを許可するためケースチェックを無効化
    'subject-case': [0],
  },
};
