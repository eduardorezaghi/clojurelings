(ns clojurelings.sequences3
  (:require [clojure.test :refer [deftest is]]))

(defn final-balance [txs]
  (reduce (fn [bal {:keys [type amount]}]
            (if (= type :credit)
              (+ bal amount)
              (- bal amount)))
          0
          txs))

(defn running-balances [deltas]
  (vec (reductions + 0 deltas)))

(defn index-by-id [items]
  (reduce (fn [acc item] (assoc acc (:id item) item))
          {}
          items))

(deftest reduce-and-reductions-test
  (is (= 70 (final-balance [{:type :credit :amount 100}
                            {:type :debit :amount 30}])))
  (is (= 0 (final-balance [])))
  (is (= [0 10 7 12] (running-balances [10 -3 5])))
  (is (= {1 {:id 1 :name "A"} 2 {:id 2 :name "B"}}
         (index-by-id [{:id 1 :name "A"} {:id 2 :name "B"}]))))
