(ns clojurelings.testing2
  (:require [clojure.test :refer [deftest is testing]]))

(defn clamp [x lo hi]
  (cond
    (< x lo) lo
    (> x hi) hi
    :else x))

(defn apply-coupon [price pct]
  (let [valid-pct (clamp pct 0 100)]
    (* price (- 1 (/ valid-pct 100)))))

(deftest tdd-bug-hunt-test
  (testing "clamp"
    (is (= 5 (clamp 5 0 10)))
    (is (= 0 (clamp -3 0 10)))
    (is (= 10 (clamp 42 0 10))))
  (testing "apply-coupon"
    (is (= 80 (apply-coupon 100 20)))
    (is (= 100 (apply-coupon 100 0)))
    (is (= 0 (apply-coupon 100 150)))
    (is (= 100 (apply-coupon 100 -10)))))
