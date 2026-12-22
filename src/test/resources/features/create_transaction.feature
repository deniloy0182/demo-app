Feature: Create a transaction

  Scenario: Create a valid transaction
    Given the transaction service is running
    When I create a transaction "Groceries" for 45.20
    Then the response status is 201
    And the response contains "Groceries"

  Scenario: New transaction appears in the list
    Given the transaction service is running
    When I create a transaction "Rent" for 1200
    And I request all transactions
    Then the response contains "Rent"