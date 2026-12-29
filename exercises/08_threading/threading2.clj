(ns clojurelings.threading2
  (:require [clojure.test :refer [deftest is]]))

;; Thread-last `->>` passes each result as the LAST argument of the next call.
;; Perfect for sequence pipelines (`filter`, `map`, `reduce`).

;; TODO: Using `->>`, compute the sum of squares of the EVEN numbers in `(range 1 11)`.
(defn sum-even-squares []
  (->> (range 1 11)
       ___))

;; TODO: Using `->>`, return the sum of `:amount` for all `:settled` transactions.
(defn settled-total [txs]
  (->> txs
       ___))

;; Don't change the tests below!
(deftest thread-last-test
  (is (= 220 (sum-even-squares)))
  (is (= 175 (settled-total [{:status :settled :amount 100}
                             {:status :pending :amount 50}
                             {:status :settled :amount 75}]))))
