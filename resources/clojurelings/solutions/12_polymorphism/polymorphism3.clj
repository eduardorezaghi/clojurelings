(ns clojurelings.polymorphism3
  (:require [clojure.test :refer [deftest is]]))

(defprotocol Balanceable
  (deposit [this amount])
  (balance [this]))

(defrecord BankAccount [id cents]
  Balanceable
  (deposit [this amount]
    (update this :cents + amount))
  (balance [_]
    cents))

(deftest records-test
  (let [acc (->BankAccount "acc-1" 100)
        acc2 (deposit acc 50)]
    (is (= "acc-1" (:id acc)))
    (is (= 100 (balance acc)))
    (is (= 150 (balance acc2)))
    (is (instance? BankAccount acc2))
    (is (= :checking (:kind (assoc acc2 :kind :checking))))))
