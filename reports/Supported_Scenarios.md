# User Stories
User Story:

1. Eu como cliente quero verificar a disponibilidade, para evitar entrar num parque cheio.
  
Acceptance criteria:

- A web app deve consumir da API para exibir o número de lugares disponíveis

- O número de lugares livres deve ser atualizado em tempo real, sem reload da web app

---

User Story:

2. Eu como cliente quero poder consultar o histórico da taxa de ocupação diária, para que possa ter uma melhor expectativa se terei lugar para estacionar.

Acceptance criteria: 

- Dados relativos à taxa de ocupação devem ser guardados numa base de dados persistente

---

User Story:

3. Eu como gestor quero ter acesso a uma dashboard, para que possa verificar o estado de cada lugar no estacionamento.

Acceptance criteria:

- A interface deve consumir os endpoints, relevantes, da API

- Deve apresentar o estado de ocupação de cada sensor

--- 

User Story:

4. Eu como gestor quero receber alertas aquando da ocorrencia de um estacionamento abusivo, para que possa atuar sobre essa infração.

Acceptance criteria:

- O tempo de estacionamento deve ser guardado e atualizado, em tempo real

- API deve fornecer endpoints para que a interface aceda ao dados relevantes

---

User Story:

5. Eu como gestor quero aceder a dados de tempo médio de ocupação e rotação de veículos, para avaliar a eficiência e otimizar a alocação do espaço.

Acceptance criteria:

---

User Story:

6. Eu como gestor quero poder, manualmente, definir estacionamentos como ocupados, para que possa alocar esse espaço para outros fins.

Acceptance criteria:

---

User Story:

7. Eu como sistema simulador quero gerar fluxos de dados de eventos de ocupação num protocolo orientado a mensagens, para testar a ingestão de dados sem hardware.

Acceptance criteria:

---

User Story:

8. Eu como gestor quero que o sistema permita registar e armazenar dados de clientes com subscrição mensal, incluindo a associação a um lugar de estacionamento exclusivo, para permitir a gestão e controlo dessas subscrições.

Acceptance criteria:

---

User Story:

9. Eu como programador externo quero poder utilizar a API, para aceder a dados do parque de estacionamento.

Acceptance criteria:

---

User Story:

10. Eu como gestor quero poder configurar os limites de tempo máximo de ocupação através da plataforma web, para ajustar dinamicamente as regras de negócio de deteção de infrações.

Acceptance criteria:
