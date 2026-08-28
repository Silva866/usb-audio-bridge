import * as React from 'react';

import { UsbAudioBridgeViewProps } from './UsbAudioBridge.types';

export default function UsbAudioBridgeView(props: UsbAudioBridgeViewProps) {
  return (
    <div>
      <iframe
        style={{ flex: 1 }}
        src={props.url}
        onLoad={() => props.onLoad({ nativeEvent: { url: props.url } })}
      />
    </div>
  );
}
