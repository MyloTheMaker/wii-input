#!/usr/bin/env python3
"""A made-up Xbox controller for the in-game check. Waits for the game to ask, then walks to the right."""
import os, subprocess, sys, time
from evdev import AbsInfo, UInput, ecodes as e
stick, trigger, hat = AbsInfo(0, -32768, 32767, 16, 128, 0), AbsInfo(0, 0, 255, 0, 0, 0), AbsInfo(0, -1, 1, 0, 0, 0)
ui = UInput({e.EV_KEY: [e.BTN_A, e.BTN_B, e.BTN_X, e.BTN_Y, e.BTN_TL, e.BTN_TR, e.BTN_SELECT, e.BTN_START, e.BTN_MODE, e.BTN_THUMBL, e.BTN_THUMBR],
    e.EV_ABS: [(e.ABS_X, stick), (e.ABS_Y, stick), (e.ABS_Z, trigger), (e.ABS_RX, stick), (e.ABS_RY, stick), (e.ABS_RZ, trigger), (e.ABS_HAT0X, hat), (e.ABS_HAT0Y, hat)]},
    name='Microsoft X-Box 360 pad', vendor=0x45e, product=0x28e, version=0x110, bustype=3)
for _ in range(6): subprocess.run(['chmod', 'a+rw', ui.device.path]); time.sleep(1) # udev takes it away again
print('pad at', ui.device.path, flush=True)
def wait(f):
    for _ in range(9000):
        if os.path.exists(f): return
        time.sleep(.1)
wait(sys.argv[1] + '/pad-go'); ui.write(e.EV_ABS, e.ABS_X, 20000); ui.syn(); time.sleep(3); ui.write(e.EV_ABS, e.ABS_X, 0); ui.syn()
wait(sys.argv[1] + '/pad-play'); ui.write(e.EV_ABS, e.ABS_X, 32000); ui.syn(); time.sleep(20); ui.write(e.EV_ABS, e.ABS_X, 0); ui.syn(); time.sleep(600)
