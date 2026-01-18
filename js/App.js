import React, { useState, useEffect } from 'react'
import { SafeAreaView, View, Text, Button } from 'react-native'
import { NativeModules } from 'react-native'
import SafeWeb from './SafeWeb'

const { KidSpace } = NativeModules

export default function App() {
  const [paid, setPaid] = useState(false)
  const [whitelist, setWhitelist] = useState(true)
  const [showWeb, setShowWeb] = useState(false)

  useEffect(() => {
    KidSpace.startBlockingService()
  }, [])

  const applyMode = (p, w) => {
    setPaid(p); setWhitelist(w)
    KidSpace.setMode(p, w)
  }

  return (
    <SafeAreaView style={{ flex: 1, padding: 16 }}>
      <Text style={{ fontSize: 20, marginBottom: 8 }}>儿童空间（React Native）</Text>
      <View style={{ flexDirection: 'row', gap: 8, marginBottom: 12 }}>
        <Button title="免费版" onPress={() => applyMode(false, whitelist)} />
        <Button title="收费版" onPress={() => applyMode(true, whitelist)} />
      </View>
      <View style={{ flexDirection: 'row', gap: 8, marginBottom: 12 }}>
        <Button title="白名单" onPress={() => applyMode(paid, true)} />
        <Button title="黑名单" onPress={() => applyMode(paid, false)} />
      </View>
      <Button title="打开安全网页" onPress={() => setShowWeb(true)} />
      {showWeb && <SafeWeb onClose={() => setShowWeb(false)} />}
    </SafeAreaView>
  )
}
