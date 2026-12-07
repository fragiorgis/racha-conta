# RachaConta

Aplicativo Android desenvolvido por Felipe Fragiorgis para a avaliação final de Programação Mobile I. O RachaConta divide uma conta em parcelas, registra a confirmação de pagamento de cada participante e mantém um histórico no dispositivo.

## Pré-requisitos

- Android Studio compatível com o Android Gradle Plugin 9.3 e Android SDK 37.
- JDK 25 para o Gradle.
- Emulador com Android 13 (API 33) ou superior.

## Execução

1. Clone o repositório e abra sua pasta no Android Studio.
2. Configure o JDK 25 em **Gradle JDK**, instale o SDK 37 pelo **SDK Manager** e sincronize o projeto.
3. Inicie o emulador pelo **Device Manager**, selecione o módulo `app` e clique em **Run**.

A interface usa Jetpack Compose e Navigation 3. O `ViewModel` gerencia o estado, e o histórico é lido e gravado em JSON local com coroutines e `kotlinx.serialization`. O aplicativo funciona sem conta, chave de API ou configuração adicional.

A licença da fonte Nunito está em [Nunito-OFL.txt](licenses/Nunito-OFL.txt).
