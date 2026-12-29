(ns clojurelings.threading2
  (:require [clojure.test :refer [deftest is]]))

(defn sum-even-squares []
  (->> (range 1 11)
       (filter even?)
       (map #(* % %))
       (reduce +)))

(defn settled-total [txs]
  (->> txs
       (filter #(= :settled (:status %)))
       (map :amount)
       (reduce + 0)))

(deftest thread-last-test
  (is (= 220 (sum-even-squares)))
  (is (= 175 (settled-total [{:status :settled :amount 100}
                             {:status :pending :amount 50}
                             {:status :settled :amount 75}]))))
