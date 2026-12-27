# Política de Privacidade — DuctFlow (`com.northfield.ductflow`)

**Data de Vigência:** 1 de janeiro de 2026  
**Desenvolvedor:** Northfield Software LTD (Maani Singh), 89 Queens Head Road, Birmingham, Reino Unido  
**Contato de Suporte:** `maanindersinghsidhu@gmail.com` · `+447821354276`  
**URL da Política Online:** [https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#ductflow](https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#ductflow)

---

## 1. Arquitetura Offline e Armazenamento Local

O DuctFlow opera **100% offline** por padrão. Todas as plantas baixas residenciais, blocos térmicos de cômodos, cálculos de carga HVAC, cronogramas de dutos Manual D, preferências e relatórios gerados (CSV, JSON e PDFs de permissão) são armazenados localmente no seu dispositivo usando Android Room (SQLite) e Jetpack DataStore. Nós não coletamos análises, telemetria comportamental ou identificadores de publicidade.

## 2. Sincronização em Nuvem e Autenticação Opcionais

Se você optar por ativar o **Login Opcional com o Google** em **Configurações e Sincronização**:
- A autenticação usa o Android Credential Manager e a Firebase Identity Platform (locatário `ductflow-xfkfg`) estritamente para associar seus projetos residenciais em backup à sua conta.
- Os documentos de projetos residenciais sincronizados são armazenados em um banco de dados Cloud Firestore isolado (`ductflow`) acessível apenas pelo UID do seu usuário autenticado.
- As ferramentas principais de engenharia Manual J e Manual D continuam 100% utilizáveis sem entrar em uma conta.

## 3. Scanner IA de Plantas e Cronograma de Janelas

Quando você seleciona explicitamente uma imagem através do **Seletor de Fotos do Android** (sem permissões) dentro do **Scanner de Plantas IA** (recurso Pro):
- A foto da planta baixa ou do cronograma de janelas selecionada é transmitida com segurança via HTTPS para a **Firebase AI Logic (`gemini-2.5-flash`)** unicamente para extrair dimensões estruturadas dos cômodos, áreas de vidro, valores R e recomendações de vazão.
- As imagens nunca são acessadas em segundo plano e nenhuma permissão ampla de armazenamento (`READ_MEDIA_IMAGES`) é solicitada.

## 4. Assinaturas e Faturamento do Google Play

As assinaturas Pro (`ductflow_pro_monthly`, `ductflow_pro_yearly` e `ductflow_pro_lifetime`) são processadas com segurança pelo **Google Play Billing**. O DuctFlow nunca vê, coleta ou armazena os dados do seu cartão de pagamento ou banco.

## 5. Exportação de Dados, Exclusão e Contato

Você pode exportar seus dados a qualquer momento em formatos abertos CSV, JSON ou PDF, ou excluir projetos/cômodos diretamente no aplicativo. Para solicitar a exclusão de dados de projetos sincronizados na nuvem ou tirar dúvidas de privacidade, entre em contato com `maanindersinghsidhu@gmail.com`.
