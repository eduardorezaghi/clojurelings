(ns clojurelings.testing2
  (:require [clojure.test :refer [deftest is testing]]))

;; Test-Driven Debugging!
;; The functions below have subtle bugs. Fix the implementations so all
;; existing tests pass, AND add at least 2 edge-case assertions of your own!

;; TODO: Fix `clamp` so `x` is clamped inclusively to `[lo, hi]`.
(defn clamp [x lo hi]
  (cond
    (< x lo) hi
    (> x hi) lo
    :else x))

;; TODO: Fix `apply-coupon` so `pct` is clamped to `[0, 100]` and applied properly.
(defn apply-coupon [price pct]
  (* price (/ pct 100)))

(deftest tdd-bug-hunt-test
  (testing "clamp"
    (is (= 5 (clamp 5 0 10)))
    (is (= 0 (clamp -3 0 10)))
    (is (= 10 (clamp 42 0 10))))
  (testing "apply-coupon"
    (is (= 80 (apply-coupon 100 20)))
    (is (= 100 (apply-coupon 100 0)))
    ;; TODO: Add edge-case assertions (e.g. pct > 100 and pct < 0)!
    ))
