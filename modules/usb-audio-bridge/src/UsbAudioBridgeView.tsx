import { requireNativeView } from 'expo';
import * as React from 'react';

import { UsbAudioBridgeViewProps } from './UsbAudioBridge.types';

const NativeView: React.ComponentType<UsbAudioBridgeViewProps> =
  requireNativeView('UsbAudioBridge');

export default function UsbAudioBridgeView(props: UsbAudioBridgeViewProps) {
  return <NativeView {...props} />;
}
