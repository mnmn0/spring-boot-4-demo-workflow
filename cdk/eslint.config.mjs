import eslint from "@eslint/js";
import prettier from "eslint-config-prettier";
import tseslint from "typescript-eslint";
import cdkPlugin from "eslint-plugin-awscdk";

export default [
  {
    ignores: ["cdk.out/", "node_modules/", "**/*.js", "**/*.d.ts", "**/*.mjs"],
  },
  eslint.configs.recommended,
  ...tseslint.configs.recommended,
  cdkPlugin.configs.recommended,
  prettier,
  {
    files: ["bin/**/*.ts", "lib/**/*.ts"],
    rules: {
      "awscdk/require-jsdoc": "off",
    },
  },
];
