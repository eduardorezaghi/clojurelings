(ns clojurelings.state1
  (:require [clojure.test :refer [deftest is]]))

(defn make-counter [start]
  (atom start))

(defn inc-counter!
  ([c] (inc-counter! c 1))
  ([c n] (swap! c + n)))

(defn reset-counter! [c]
  (reset! c 0))

(deftest atoms-test
  (let [c (make-counter 10)]
    (is (= 10 @c))
    (is (= 11 (inc-counter! c)))
    (is (= 16 (inc-counter! c 5)))
    (is (= 16 @c))
    (is (= 0 (reset-counter! c)))
    (is (= 0 @c))))
