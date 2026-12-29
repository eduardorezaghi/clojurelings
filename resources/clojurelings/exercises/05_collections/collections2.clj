(ns clojurelings.collections2
  (:require [clojure.test :refer [deftest is]]))

;; Maps `{:k v}` are immutable persistent data structures.
;; `assoc`, `dissoc`, `update`, and `merge` always return a NEW map—the
;; original value never changes!

;; TODO: Add `:active true` to `account`.
(defn activate [account]
  ___)

;; TODO: Remove `:temp-token` from `account`.
(defn clear-token [account]
  ___)

;; TODO: Increment `:balance` by `amount` using `update`.
(defn credit [account amount]
  ___)

;; TODO: Return `:nickname` from `account`, defaulting to `"Anonymous"`.
(defn display-name [account]
  ___)

;; Don't change the tests below!
(deftest maps-immutability-test
  (let [acc {:id 1 :balance 100 :temp-token "xyz"}]
    (is (= {:id 1 :balance 100 :temp-token "xyz" :active true}
           (activate acc)))
    (is (= {:id 1 :balance 100}
           (clear-token acc)))
    (is (= {:id 1 :balance 150 :temp-token "xyz"}
           (credit acc 50)))
    ;; Original map is untouched!
    (is (= 100 (:balance acc)))
    (is (= "Anonymous" (display-name acc)))
    (is (= "Ada" (display-name (assoc acc :nickname "Ada"))))))
