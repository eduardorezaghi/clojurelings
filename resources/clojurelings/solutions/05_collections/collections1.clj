(ns clojurelings.collections1
  (:require [clojure.test :refer [deftest is]]))

(def vec-with-4 (conj [1 2 3] 4))
(def list-with-0 (conj '(1 2 3) 0))
(def third-item (nth [:a :b :c :d] 2))
(def middle-slice (subvec [10 20 30 40 50] 1 4))

(deftest vectors-and-lists-test
  (is (= [1 2 3 4] vec-with-4))
  (is (= '(0 1 2 3) list-with-0))
  (is (= :c third-item))
  (is (= [20 30 40] middle-slice)))
