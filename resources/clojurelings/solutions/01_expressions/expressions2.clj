(ns clojurelings.expressions2
  (:require [clojure.test :refer [deftest is]]))

(def exact-sum (+ 1/3 1/6))
(def currency :USD)
(def nothing nil)
(def is-ratio? (ratio? exact-sum))

(deftest literals-test
  (is (= 1/2 exact-sum))
  (is (true? is-ratio?))
  (is (= :USD currency))
  (is (keyword? currency))
  (is (nil? nothing)))
