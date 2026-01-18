import React from 'react'
import { View, Button } from 'react-native'
import { WebView } from 'react-native-webview'

const allowed = new Set(['www.wikipedia.org', 'www.google.com'])

export default function SafeWeb({ onClose }) {
  return (
    <View style={{ flex: 1, marginTop: 12 }}>
      <Button title="关闭" onPress={onClose} />
      <WebView
        source={{ uri: 'https://www.wikipedia.org' }}
        onShouldStartLoadWithRequest={req => {
          try { return allowed.has(new URL(req.url).host) } catch { return false }
        }}
      />
    </View>
  )
}
