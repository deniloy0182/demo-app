Feature: List transactions

  Scenario: Get all transactions
    Given the transaction service is running
    When I request all transactions
    Then the response status is 200
    And the response contains "Coffee"