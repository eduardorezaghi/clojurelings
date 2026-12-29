(ns clojurelings.errors2
  (:require [clojure.test :refer [deftest is]]))

(defn withdraw [balance amount]
  (cond
    (<= amount 0)
    (throw (ex-info "Amount must be positive"
                    {:code :invalid-amount :amount amount}))
    (> amount balance)
    (throw (ex-info "Insufficient funds"
                    {:code :insufficient-funds :balance balance :amount amount}))
    :else
    (- balance amount)))

(deftest ex-info-test
  (is (= 70 (withdraw 100 30)))
  (let [ex (try (withdraw 100 -5) (catch clojure.lang.ExceptionInfo e e))]
    (is (= "Amount must be positive" (ex-message ex)))
    (is (= {:code :invalid-amount :amount -5} (ex-data ex))))
  (let [ex (try (withdraw 50 80) (catch clojure.lang.ExceptionInfo e e))]
    (is (= "Insufficient funds" (ex-message ex)))
    (is (= {:code :insufficient-funds :balance 50 :amount 80} (ex-data ex)))))
