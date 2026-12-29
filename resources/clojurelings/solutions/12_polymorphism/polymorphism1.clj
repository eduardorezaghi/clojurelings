(ns clojurelings.polymorphism1
  (:require [clojure.test :refer [deftest is]]))

(defmulti area :shape)

(defmethod area :rect [{:keys [w h]}]
  (* w h))

(defmethod area :circle [{:keys [r]}]
  (* Math/PI r r))

(defmethod area :default [_]
  0)

(deftest multimethods-test
  (is (= 20 (area {:shape :rect :w 4 :h 5})))
  (is (< (Math/abs (- 78.5398 (area {:shape :circle :r 5}))) 0.01))
  (is (= 0 (area {:shape :triangle}))))
