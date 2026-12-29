(ns clojurelings.testing1
  (:require [clojure.test :refer [are deftest is testing]]))

(defn is-even? [n]
  (zero? (mod n 2)))

(defn divide [a b]
  (when (zero? b)
    (throw (ex-info "Cannot divide by zero" {:a a :b b})))
  (/ a b))

(deftest my-first-tests
  (testing "is-even?"
    (is (true? (is-even? 4)))
    (is (false? (is-even? 7)))
    (are [n expected] (= expected (is-even? n))
      0 true
      -2 true
      -3 false))
  (testing "divide"
    (is (= 5 (divide 10 2)))
    (is (thrown-with-msg? clojure.lang.ExceptionInfo #"divide by zero"
                          (divide 10 0)))))
