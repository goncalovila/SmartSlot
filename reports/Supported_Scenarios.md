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

5. Eu como responsável do estacionamento quero receber dados estatísticos, para que possa fazer decisões mais informadas.

---

6. Eu como responsável do estacionamento quero poder adicionar subscrições mensais e lugares exclusivos, para melhor gestão dos mesmos.

---

7. Eu como administrador quero receber alertas aquando da ocorrencia de um estacionamento indevido/abusivo, para que possa agilizar a resolução do problema.

---

8. Eu como responsável do estacionamento quero poder, manualmente, definir estacionamentos como ocupados, para que possa alocar esse espaço para outros fins.

---

9. Eu como responsável do estacionamento quero ter acesso a uma dashboard, onde posso consultar dados estatísticos, em tempo real