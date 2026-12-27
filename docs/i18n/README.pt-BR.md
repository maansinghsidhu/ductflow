# DuctFlow (`com.northfield.ductflow`)

**DuctFlow** é um estúdio profissional offline de estimativa de carga térmica residencial ACCA Manual J e dimensionamento de dutos Manual D por atrito igual, criado para empreiteiros de HVAC, inspetores mecânicos e técnicos de campo.

---

## Arquitetura de Estúdio CAD Térmico Limpo

- **Canvas Espacial de Zonas**: Espaço de trabalho interativo de blocos térmicos de cômodos com zoom e pan, mapeando cargas de envoltória, coeficientes de ganho solar (SHGC), infiltração e ganhos internos.
- **Dial Digital Ductulator Interativo**: Régua de cálculo circular personalizada no Compose que sincroniza vazão de ar (CFM), diâmetros redondos/retangulares equivalentes, taxa de atrito ($IWC / 100\text{ ft}$) e velocidade do ar (FPM) com avisos de ruído.
- **Arquitetura de 2 Níveis Sem Faturamento**: Nível gratuito offline totalmente funcional com edição de blocos térmicos multi-cômodo e exportação de cronograma de fabricação em CSV; o nível Pro desbloqueia varredura IA de plantas com Firebase, relatórios PDF profissionais e sincronização em nuvem.

---

## Equações de Engenharia Manual J e Manual D

### 1. Carga de Bloco de Pico Manual J
$$\dot{q}_{\text{total}} = \dot{q}_{\text{cond}} + \dot{q}_{\text{solar}} + \dot{q}_{\text{inf}} + \dot{q}_{\text{internal}}$$
- **Transmissão Condutiva**: $\dot{q}_{\text{cond}} = U \cdot A \cdot \Delta T_{\text{equivalent}}$
- **Ganho Solar por Janelas**: $\dot{q}_{\text{solar}} = A_{\text{fen}} \cdot \text{SHGC} \cdot \text{CLGF}$
- **Infiltração e Ventilação**: $\dot{q}_{\text{sens}} = 1.08 \cdot \text{CFM} \cdot \Delta T$, $\dot{q}_{\text{lat}} = 4.84 \cdot \text{CFM} \cdot \Delta W$

### 2. Dimensionamento de Dutos por Atrito Igual Manual D
- **Darcy-Weisbach / Atrito de Darcy**: $\Delta P_f = f \cdot \left(\frac{L}{D_h}\right) \cdot \left(\frac{\rho v^2}{2}\right)$
- **Diâmetro Retangular Equivalente**: 
$$D_e = 1.30 \cdot \frac{(a \cdot b)^{0.625}}{(a + b)^{0.25}}$$

---

## Política de Privacidade e Resumo de Código Aberto

- **Política de Privacidade**: [https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#ductflow](https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#ductflow)
- **Política de Dados**: Zero rastreamento, zero telemetria e zero cadastros obrigatórios na distribuição FOSS. Google Auth opcional e sincronização com Cloud Firestore para backups de projetos Pro multi-dispositivo.

---

## Instruções de Compilação

```bash
# Clonar e compilar APK de depuração
git clone https://github.com/northfield-software-ltd/ductflow.git
cd ductflow
./gradlew assembleFossDebug
```

© 2026 Northfield Software LTD. Licenciado sob a Licença Apache-2.0.
