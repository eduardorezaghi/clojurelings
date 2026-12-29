(ns clojurelings.errors2
  (:require [clojure.test :refer [deftest is]]))

;; Idiomatic Clojure avoids custom exception class hierarchies.
;; Instead, attach a plain data map with `(ex-info message data-map)` and
;; read it back with `ex-message` and `ex-data`.

;; TODO: Implement `(withdraw balance amount)`:
;; - If `(<= amount 0)`, throw `(ex-info "Amount must be positive" {:code :invalid-amount :amount amount})`.
;; - If `(> amount balance)`, throw `(ex-info "Insufficient funds" {:code :insufficient-funds :balance balance :amount amount})`.
;; - Otherwise return `(- balance amount)`.
(defn withdraw [balance amount]
  ___)

;; Don't change the tests below!
(deftest ex-info-test
  (is (= 70 (withdraw 100 30)))
  (let [ex (try (withdraw 100 -5) (catch clojure.lang.ExceptionInfo e e))]
    (is (= "Amount must be positive" (ex-message ex)))
    (is (= {:code :invalid-amount :amount -5} (ex-data ex))))
  (let [ex (try (withdraw 50 80) (catch clojure.lang.ExceptionInfo e e))]
    (is (= "Insufficient funds" (ex-message ex)))
    (is (= {:code :insufficient-funds :balance 50 :amount 80} (ex-data ex)))))
