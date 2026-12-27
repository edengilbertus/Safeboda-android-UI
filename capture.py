from pathlib import Path
import subprocess, re, time
import xml.etree.ElementTree as ET

def adb(*args):
    return subprocess.check_output(['adb', *args], timeout=45)

def shell(*args):
    return adb('shell', *args).decode().strip()

out = Path('gallery')
out.mkdir(exist_ok=True)
def screen(name):
    assert 'dev.edengilbertus.bodademo' in shell('dumpsys','window','windows') or 'bodademo' in shell('dumpsys','activity','activities')
    (out / (name+'.png')).write_bytes(adb('exec-out','screencap','-p'))

def find(label):
    for attempt in range(4):
        shell('uiautomator','dump','/sdcard/view.xml')
        root = ET.fromstring(adb('exec-out','cat','/sdcard/view.xml'))
        for node in root.iter('node'):
            if node.get('text') == label or (label == 'theme toggle' and node.get('checkable') == 'true' and node.get('class') == 'android.view.View'):
                x,y,r,b = map(int,re.findall(r'\d+',node.get('bounds')))
                if b>y:
                    return str((x+r)//2),str((y+b)//2)
        print(label,[(e.get('text'),e.get('class')) for e in root.iter('node') if e.get('text') or e.get('checkable')=='true'],flush=True)
        if label.startswith('Confirm demo boda'):
            shell('input','swipe','530','1700','530','780','350')
    screen('failure')
    raise RuntimeError(label)

def tap(label):
    shell('input','tap',*find(label))

def capture(name,label):
    find(label)
    screen(name)

shell('wm','size','1080x2400')
shell('wm','density','400')
shell('input','keyevent','KEYCODE_WAKEUP')
shell('wm','dismiss-keyguard')
adb('install','-r',str(next(Path('apk').rglob('*.apk'))))
shell('am','start','-W','-n','dev.edengilbertus.bodademo/.MainActivity')
capture('welcome','Around Kampala')
for label in ['Try the passenger demo','Use sample account','Confirm demo code']:
    tap(label)
capture('home','Choose a service')
tap('Makerere')
capture('booking','Confirm demo boda')
for label in ['Confirm demo boda','Match driver','Arrive at pickup','Start trip']:
    tap(label)
capture('trip','Reach destination')
tap('Reach destination')
tap('Finish trip')
capture('receipt','Return home')
tap('Return home')
tap('Data')
capture('data','Simulate payment of UGX 2,000')
tap('Simulate payment of UGX 2,000')
tap('Return home')
tap('Wallet')
tap('Add UGX 10,000 in demo')
capture('wallet','Recent transactions')
tap('Account')
tap('theme toggle')
tap('Home')
capture('dark','Choose a service')
