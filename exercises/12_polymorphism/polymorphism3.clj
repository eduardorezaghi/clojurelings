(ns clojurelings.polymorphism3
  (:require [clojure.test :refer [deftest is]]))

;; `defrecord` defines an immutable domain type that implements protocols
;; directly AND behaves like a persistent Clojure map (`:field`, `assoc`, `update`).

(defprotocol Balanceable
  (deposit [this amount])
  (balance [this]))

;; TODO: Define `(defrecord BankAccount [id cents] ...)` implementing `Balanceable`:
;; - `(deposit [this amount])` returns a new `BankAccount` with `:cents` increased by `amount`
;; - `(balance [this])` returns `cents`.
___

;; Don't change the tests below!
(deftest records-test
  (let [acc (->BankAccount "acc-1" 100)
        acc2 (deposit acc 50)]
    (is (= "acc-1" (:id acc)))
    (is (= 100 (balance acc)))
    (is (= 150 (balance acc2)))
    (is (instance? BankAccount acc2))
    (is (= :checking (:kind (assoc acc2 :kind :checking))))))
