Feature: Reject invalid transactions

  Scenario Outline: Amount must be positive
    Given the transaction service is running
    When I create a transaction "<description>" for <amount>
    Then the response status is 400

    Examples:
      | description | amount |
      | Refund      | -50    |
      | Zero        | 0      |