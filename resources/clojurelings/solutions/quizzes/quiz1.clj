(ns clojurelings.quiz1
  (:require [clojure.test :refer [deftest is]]))

(defn calculate-price-of-apples [qty]
  (if (> qty 40)
    qty
    (* qty 2)))

(defn transfer-fee
  ([amount-cents] (transfer-fee amount-cents :standard))
  ([amount-cents tier]
   (cond
     (= tier :vip) 0
     (<= amount-cents 10000) 0
     :else (min 2500 (quot (* amount-cents 2) 100)))))

(deftest quiz1-test
  (is (= 70 (calculate-price-of-apples 35)))
  (is (= 80 (calculate-price-of-apples 40)))
  (is (= 41 (calculate-price-of-apples 41)))
  (is (= 65 (calculate-price-of-apples 65)))

  (is (= 0 (transfer-fee 50000 :vip)))
  (is (= 0 (transfer-fee 10000)))
  (is (= 0 (transfer-fee 5000 :standard)))
  (is (= 400 (transfer-fee 20000)))
  (is (= 2500 (transfer-fee 500000 :standard))))
