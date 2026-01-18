const { getDefaultConfig, mergeConfig } = require("@react-native/metro-config");
/** @type {import('metro-config').MetroConfig} */
const config = {
  resolver: {
    sourceExts: ["js", "json", "jsx"],
  },
};
module.exports = mergeConfig(getDefaultConfig(__dirname), config);
