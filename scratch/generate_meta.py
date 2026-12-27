import os

locales = ['en-US', 'es-ES', 'pt-BR', 'fr-FR', 'de-DE', 'it-IT', 'ja-JP', 'ko-KR', 'zh-CN', 'hi-IN', 'id', 'tr-TR', 'ar']
titles = {
    'en-US': 'DuctFlow: HVAC Load & Duct',
    'es-ES': 'DuctFlow: Cargas y Ductos',
    'pt-BR': 'DuctFlow: Carga e Dutos',
    'fr-FR': 'DuctFlow: Charge et Gaines',
    'de-DE': 'DuctFlow: HLK-Last & Kanäle',
    'it-IT': 'DuctFlow: Carichi e Condotti',
    'ja-JP': 'DuctFlow: 暖房冷房負荷＆ダクト',
    'ko-KR': 'DuctFlow: HVAC 부하 및 덕트',
    'zh-CN': 'DuctFlow: 暖通负荷与风管计算',
    'hi-IN': 'DuctFlow: HVAC लोड और डक्ट',
    'id': 'DuctFlow: Beban & Saluran HVAC',
    'tr-TR': 'DuctFlow: HVAC Yük ve Kanal',
    'ar': 'DuctFlow: أحمال ومجاري تكييف'
}
shorts = {
    'en-US': 'Offline Manual J HVAC block-load BTU & Manual D Ductulator studio for field pros',
    'es-ES': 'Estudio offline Manual J BTU y Ductulator Manual D para técnicos HVAC',
    'pt-BR': 'Estudio offline Manual J BTU e Ductulator Manual D para profissionais HVAC',
    'fr-FR': 'Studio offline Manual J BTU et Ductulator Manual D pour pros HVAC',
    'de-DE': 'Offline Manual J BTU und Manual D Ductulator Studio für HLK-Profis',
    'it-IT': 'Studio offline Manual J BTU e Ductulator Manual D per professionisti HVAC',
    'ja-JP': '現場向けオフラインManual J BTU負荷＆Manual Dダクトレーター',
    'ko-KR': '현장 전문가를 위한 오프라인 Manual J BTU 부하 및 Manual D 덕레이터',
    'zh-CN': '面向现场专业人员的离线 Manual J BTU 负荷与 Manual D 风管计算工坊',
    'hi-IN': 'Offline Manual J BTU load & Manual D Ductulator for field pros',
    'id': 'Studio offline beban BTU Manual J & Ductulator Manual D untuk teknisi HVAC',
    'tr-TR': 'Saha uzmanları için çevrimdışı Manual J BTU yükü ve Manual D Ductulator stüdyosu',
    'ar': 'استوديو أحمال BTU ومجاري الهواء Manual D دون اتصال لمهندسي التكييف'
}

base_dir = r'D:\App Factory\apps\ductflow\fastlane\metadata\android'

for loc in locales:
    d = os.path.join(base_dir, loc)
    chg_d = os.path.join(d, 'changelogs')
    os.makedirs(chg_d, exist_ok=True)
    
    t = titles[loc]
    s = shorts[loc]
    
    with open(os.path.join(d, 'title.txt'), 'w', encoding='utf-8') as f:
        f.write(t)
    with open(os.path.join(d, 'short_description.txt'), 'w', encoding='utf-8') as f:
        f.write(s)
        
    full = ('DuctFlow is the definitive offline-first ACCA Manual J residential block-load BTU '
            'estimator and equal-friction Manual D duct sizing studio built specifically for HVAC '
            'contractors, mechanical inspectors, and field technicians. Designed around a spatial '
            'pan-and-zoom floor-zone canvas and an interactive dual-ring digital Ductulator dial, '
            'DuctFlow calculates conductive delta-T, solar fenestration SHGC, infiltration, and '
            'internal gains instantly without cloud dependency. Export sheet-metal CSV fabrication '
            'schedules or generate professional permit-ready PDF reports on-site. Powered by optional '
            'Firebase AI Logic for blueprint floorplan scanning and cloud estimator sync via Firebase '
            'Auth + Cloud Firestore. Privacy Policy: https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#ductflow')
    with open(os.path.join(d, 'full_description.txt'), 'w', encoding='utf-8') as f:
        f.write(full)
        
    chg = ('Initial release of DuctFlow: offline ACCA Manual J block-load BTU calculations, '
           'interactive equal-friction Ductulator dial, spatial floor-zone canvas, CSV schedule '
           'export, and AI floorplan blueprint scanner.')
    with open(os.path.join(chg_d, '10000.txt'), 'w', encoding='utf-8') as f:
        f.write(chg)
        
    print(f"Locale: {loc} | TitleLen: {len(t)} (<=30) | ShortLen: {len(s)} (<=80)")
    assert len(t) <= 30, f"Title too long: {loc} ({len(t)})"
    assert len(s) <= 80, f"Short description too long: {loc} ({len(s)})"
print("SUCCESS")
