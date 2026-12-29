(ns clojurelings.sequences3
  (:require [clojure.test :refer [deftest is]]))

;; `reduce` folds a sequence into a single value (a number, a map, a vector...).
;; `reductions` returns a lazy sequence of every intermediate accumulator state.

;; TODO: Given `txs` like `[{:type :credit :amount 100} {:type :debit :amount 30}]`,
;; compute the final balance starting from 0.
(defn final-balance [txs]
  ___)

;; TODO: Return a vector of running balances starting from 0 using `reductions`.
;; Example: `[10 -3 5]` -> `[0 10 7 12]`.
(defn running-balances [deltas]
  ___)

;; TODO: Index a sequence of maps by their `:id` key using `reduce`.
;; Example: `[{:id 1 :name "A"} {:id 2 :name "B"}]` -> `{1 {:id 1 :name "A"} 2 {:id 2 :name "B"}}`.
(defn index-by-id [items]
  ___)

;; Don't change the tests below!
(deftest reduce-and-reductions-test
  (is (= 70 (final-balance [{:type :credit :amount 100}
                            {:type :debit :amount 30}])))
  (is (= 0 (final-balance [])))
  (is (= [0 10 7 12] (running-balances [10 -3 5])))
  (is (= {1 {:id 1 :name "A"} 2 {:id 2 :name "B"}}
         (index-by-id [{:id 1 :name "A"} {:id 2 :name "B"}]))))
